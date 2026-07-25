#import "RNDatePicker.h"

#import <React/RCTConversions.h>
#import <react/renderer/components/RNDatePickerSpecs/ComponentDescriptors.h>
#import <react/renderer/components/RNDatePickerSpecs/EventEmitters.h>
#import <react/renderer/components/RNDatePickerSpecs/Props.h>
#import <react/renderer/components/RNDatePickerSpecs/RCTComponentViewHelpers.h>

#import "RCTFabricComponentsPlugins.h"

using namespace facebook::react;

namespace {

NSDate *dateFromEpochMilliseconds(double milliseconds)
{
  return [NSDate dateWithTimeIntervalSince1970:milliseconds / 1000.0];
}

UIDatePickerMode datePickerModeFromProp(RNDatePickerMode mode)
{
  switch (mode) {
    case RNDatePickerMode::Date:
      return UIDatePickerModeDate;
    case RNDatePickerMode::Time:
      return UIDatePickerModeTime;
    case RNDatePickerMode::Datetime:
      return UIDatePickerModeDateAndTime;
  }
  abort();
}

UIUserInterfaceStyle interfaceStyleFromProp(RNDatePickerTheme theme)
{
  switch (theme) {
    case RNDatePickerTheme::Light:
      return UIUserInterfaceStyleLight;
    case RNDatePickerTheme::Dark:
      return UIUserInterfaceStyleDark;
    case RNDatePickerTheme::Auto:
      return UIUserInterfaceStyleUnspecified;
  }
  abort();
}

} // namespace

@interface RNDatePicker () <RCTRNDatePickerViewProtocol>
@end

@implementation RNDatePicker {
  UIView *_container;
  UIDatePicker *_picker;
}

+ (ComponentDescriptorProvider)componentDescriptorProvider
{
  return concreteComponentDescriptorProvider<RNDatePickerComponentDescriptor>();
}

- (instancetype)initWithFrame:(CGRect)frame
{
  if ((self = [super initWithFrame:frame])) {
    static const auto defaultProps = std::make_shared<const RNDatePickerProps>();
    _props = defaultProps;

    _container = [UIView new];
    _container.clipsToBounds = YES;

    _picker = [UIDatePicker new];
    _picker.calendar = [NSCalendar calendarWithIdentifier:NSCalendarIdentifierGregorian];
    _picker.datePickerMode = UIDatePickerModeDateAndTime;
    _picker.minuteInterval = 1;
    _picker.preferredDatePickerStyle = UIDatePickerStyleWheels;
    _picker.translatesAutoresizingMaskIntoConstraints = NO;
    [_picker addTarget:self
                action:@selector(didChange:)
      forControlEvents:UIControlEventValueChanged];

    [_container addSubview:_picker];
    [NSLayoutConstraint activateConstraints:@[
      [_picker.leadingAnchor constraintEqualToAnchor:_container.leadingAnchor],
      [_picker.trailingAnchor constraintEqualToAnchor:_container.trailingAnchor],
      [_picker.topAnchor constraintEqualToAnchor:_container.topAnchor],
      [_picker.bottomAnchor constraintEqualToAnchor:_container.bottomAnchor],
    ]];

    self.contentView = _container;
  }
  return self;
}

- (void)updateProps:(Props::Shared const &)props
           oldProps:(Props::Shared const &)oldProps
{
  const bool initialUpdate = oldProps == nullptr;
  const auto &previous = *std::static_pointer_cast<const RNDatePickerProps>(
      oldProps ? oldProps : _props);
  const auto &next = *std::static_pointer_cast<const RNDatePickerProps>(props);

  if (initialUpdate || previous.mode != next.mode) {
    _picker.datePickerMode = datePickerModeFromProp(next.mode);
  }

  if (initialUpdate || previous.locale != next.locale) {
    _picker.locale =
        next.locale.empty()
        ? nil
        : [NSLocale localeWithLocaleIdentifier:RCTNSStringFromString(next.locale)];
  }

  if (initialUpdate || previous.timeZoneName != next.timeZoneName) {
    _picker.timeZone =
        next.timeZoneName.empty()
        ? nil
        : [NSTimeZone timeZoneWithName:RCTNSStringFromString(next.timeZoneName)];
  }

  const bool minimumChanged = initialUpdate ||
      previous.hasMinimumDate != next.hasMinimumDate ||
      previous.minimumDate != next.minimumDate;
  const bool maximumChanged = initialUpdate ||
      previous.hasMaximumDate != next.hasMaximumDate ||
      previous.maximumDate != next.maximumDate;
  if (minimumChanged || maximumChanged) {
    _picker.minimumDate = nil;
    _picker.maximumDate = nil;
    if (next.hasMinimumDate) {
      _picker.minimumDate = dateFromEpochMilliseconds(next.minimumDate);
    }
    if (next.hasMaximumDate) {
      _picker.maximumDate = dateFromEpochMilliseconds(next.maximumDate);
    }
  }

  if (initialUpdate || previous.minuteInterval != next.minuteInterval ||
      previous.mode != next.mode) {
    _picker.minuteInterval = next.minuteInterval;
  }

  if (initialUpdate || previous.theme != next.theme) {
    const UIUserInterfaceStyle style = interfaceStyleFromProp(next.theme);
    self.overrideUserInterfaceStyle = style;
    _container.overrideUserInterfaceStyle = style;
    _picker.overrideUserInterfaceStyle = style;
  }

  if (initialUpdate || previous.date != next.date || minimumChanged ||
      maximumChanged) {
    NSDate *date = dateFromEpochMilliseconds(next.date);
    if (_picker.minimumDate && [date compare:_picker.minimumDate] == NSOrderedAscending) {
      date = _picker.minimumDate;
    }
    if (_picker.maximumDate && [date compare:_picker.maximumDate] == NSOrderedDescending) {
      date = _picker.maximumDate;
    }
    [_picker setDate:date animated:NO];
  }

  [super updateProps:props oldProps:oldProps];
}

- (void)didChange:(UIDatePicker *)sender
{
  const auto emitter =
      std::dynamic_pointer_cast<const RNDatePickerEventEmitter>(_eventEmitter);
  if (emitter) {
    emitter->onChange(
        RNDatePickerEventEmitter::OnChange{
            .timestamp = sender.date.timeIntervalSince1970 * 1000.0,
        });
  }
}

@end

Class<RCTComponentViewProtocol> RNDatePickerCls(void)
{
  return RNDatePicker.class;
}
